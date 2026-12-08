using Microsoft.AspNetCore.Hosting;
using Microsoft.AspNetCore.Hosting.Server;
using Microsoft.AspNetCore.Hosting.Server.Features;
using Microsoft.AspNetCore.Mvc.Testing;
using Microsoft.Extensions.DependencyInjection;
using Microsoft.Extensions.DependencyInjection.Extensions;
using Microsoft.Extensions.Hosting;
using MyCompany.MyGreeter.Backend.Core.Services.External;
using MyCompany.MyGreeter.Backend.Tests.Component;
using PactNet.Infrastructure.Outputters;
using PactNet.Verifier;
using System.Net;
using System.Text.Json;
using Xunit;
using Xunit.Abstractions;

namespace MyCompany.MyGreeter.Backend.Tests.Contract;

/// <summary>
/// Replays the frontend consumer contract against the in-process provider, with an in-memory
/// database and a fake JSONPlaceholder that the provider states program. Fails the build if the
/// backend drifts from the contract.
///
/// <para>The provider is hosted on a real Kestrel TCP port (not the in-memory <c>TestServer</c>):
/// PactNet's verifier is the native Rust <c>libpact_ffi</c>, which sends real HTTP over a socket,
/// so it cannot reach an in-memory test server.</para>
///
/// <para>Test-layer separation is by namespace: suites select with
/// <c>--filter "FullyQualifiedName~...Tests.Contract"</c>.</para>
/// </summary>
public class BackendPactVerificationTest : IDisposable
{
    private readonly ITestOutputHelper _output;
    private readonly KestrelWebApplicationFactory _factory = new();
    private readonly HttpListener _stateListener = new();
    private readonly Thread _stateThread;
    private readonly int _statePort;
    private volatile bool _running = true;

    public BackendPactVerificationTest(ITestOutputHelper output)
    {
        _output = output;

        // A standalone HttpListener serves /_pact/provider-states.
        _statePort = FindFreePort();
        _stateListener.Prefixes.Add($"http://127.0.0.1:{_statePort}/");
        _stateListener.Start();

        _stateThread = new Thread(ServeProviderStates) { IsBackground = true };
        _stateThread.Start();
    }

    [Fact]
    public void Verify()
    {
        var pactPath = Path.GetFullPath(
            Path.Combine(AppContext.BaseDirectory,
                "../../../../../../../contracts/frontend-backend.json"));

        var config = new PactVerifierConfig
        {
            Outputters = new List<IOutput> { new XUnitOutput(_output) },
        };

        new PactVerifier("backend", config)
            .WithHttpEndpoint(new Uri(_factory.ServerAddress))
            .WithFileSource(new FileInfo(pactPath))
            .WithProviderStateUrl(new Uri($"http://127.0.0.1:{_statePort}/"))
            .Verify();
    }

    public void Dispose()
    {
        _running = false;
        _stateListener.Stop();
        _factory.Dispose();
        GC.SuppressFinalize(this);
    }

    // --- Provider-states HTTP listener ---

    private void ServeProviderStates()
    {
        while (_running)
        {
            HttpListenerContext ctx;
            try { ctx = _stateListener.GetContext(); }
            catch (HttpListenerException) { break; }
            catch (ObjectDisposedException) { break; }

            using var body = new StreamReader(ctx.Request.InputStream);
            var doc = JsonDocument.Parse(body.ReadToEnd());
            var state = doc.RootElement.GetProperty("state").GetString() ?? string.Empty;
            var action = doc.RootElement.TryGetProperty("action", out var a) ? a.GetString() : "setup";

            if (action == "setup")
            {
                ApplyState(state);
            }

            ctx.Response.StatusCode = 200;
            ctx.Response.Close();
        }
    }

    private void ApplyState(string state)
    {
        switch (state)
        {
            case "user 1 exists":
                _factory.JsonPlaceholder.WithUser("1", "Leanne Graham");
                break;
        }
    }

    private static int FindFreePort()
    {
        var listener = new System.Net.Sockets.TcpListener(IPAddress.Loopback, 0);
        listener.Start();
        var port = ((IPEndPoint)listener.LocalEndpoint).Port;
        listener.Stop();
        return port;
    }

    /// <summary>
    /// Hosts the provider on a real Kestrel server bound to a free loopback port, so PactNet's
    /// native verifier can reach it over a real socket. Follows the documented ASP.NET Core "test
    /// with a real Kestrel server" pattern: build the TestServer host, then re-build the same
    /// configured host using Kestrel and start it.
    /// </summary>
    private sealed class KestrelWebApplicationFactory : WebApplicationFactory<Program>
    {
        private readonly string _databaseName = "PactDb-" + Guid.NewGuid();
        private IHost? _kestrelHost;

        /// <summary>The users the fake JSONPlaceholder knows; any other id is reported as missing.</summary>
        public FakeJsonPlaceholderClient JsonPlaceholder { get; } = new();

        /// <summary>The real <c>http://127.0.0.1:&lt;port&gt;</c> address Kestrel bound to.</summary>
        public string ServerAddress
        {
            get
            {
                EnsureServer();
                return ClientOptions.BaseAddress.ToString();
            }
        }

        private void EnsureServer()
        {
            if (_kestrelHost is null)
                using (CreateDefaultClient()) { }
        }

        protected override void ConfigureWebHost(IWebHostBuilder builder)
        {
            builder.ConfigureServices(services =>
            {
                MyGreeterWebApplicationFactory.UseInMemoryDatabase(services, _databaseName);
                services.RemoveAll<IJsonPlaceholderClient>();
                services.AddSingleton<IJsonPlaceholderClient>(JsonPlaceholder);
            });
        }

        protected override IHost CreateHost(IHostBuilder builder)
        {
            // Build the TestServer host first, before switching the builder to Kestrel.
            var testHost = builder.Build();

            // Re-build the same configured host on Kestrel, bound to a free loopback port.
            builder.ConfigureWebHost(webHostBuilder =>
                webHostBuilder.UseKestrel().UseUrls("http://127.0.0.1:0"));
            _kestrelHost = builder.Build();
            _kestrelHost.Start();

            // Publish the dynamically-assigned Kestrel address so ServerAddress / clients use it.
            // Replace any all-interfaces binding (0.0.0.0) with loopback: 0.0.0.0 is not a
            // valid connection target on Windows, causing the PactNet verifier to fail.
            var addresses = _kestrelHost.Services.GetRequiredService<IServer>()
                .Features.Get<IServerAddressesFeature>();
            ClientOptions.BaseAddress = addresses!.Addresses
                .Select(a => new Uri(a.Replace("://0.0.0.0:", "://127.0.0.1:", StringComparison.Ordinal)))
                .Last();

            testHost.Start();
            return testHost;
        }

        protected override void Dispose(bool disposing)
        {
            base.Dispose(disposing);
            if (disposing)
                _kestrelHost?.Dispose();
        }
    }

    /// <summary>Routes the Pact native verifier output to xUnit's test output.</summary>
    private sealed class XUnitOutput : IOutput
    {
        private readonly ITestOutputHelper _output;

        public XUnitOutput(ITestOutputHelper output) => _output = output;

        public void WriteLine(string line) => _output.WriteLine(line);
    }
}
