using System.Net;
using System.Text;
using Microsoft.Extensions.Configuration;
using MyCompany.MyGreeter.Backend.Core.Exceptions;
using MyCompany.MyGreeter.Backend.Core.Services.External;
using Xunit;

namespace MyCompany.MyGreeter.Backend.Tests.Unit;

/// <summary>Runs the client against a handler standing in for JSONPlaceholder over HTTP.</summary>
public class JsonPlaceholderClientTests
{
    private readonly JsonPlaceholderClient _client;

    public JsonPlaceholderClientTests()
    {
        var handler = new StubJsonPlaceholderHandler()
            .Returns("/users/1", HttpStatusCode.OK, "{\"id\":1,\"name\":\"Leanne Graham\",\"username\":\"Bret\"}")
            .Returns("/users/9999", HttpStatusCode.NotFound, "{}")
            .Returns("/users/500", HttpStatusCode.ServiceUnavailable, "{}");
        var configuration = new ConfigurationBuilder()
            .AddInMemoryCollection(new Dictionary<string, string?> { ["JsonPlaceholder:Url"] = "http://jsonplaceholder.test" })
            .Build();
        _client = new JsonPlaceholderClient(new HttpClient(handler), configuration);
    }

    [Fact]
    public async Task ReadsTheUserName()
    {
        Assert.Equal("Leanne Graham", await _client.GetUserNameAsync("1"));
    }

    [Fact]
    public async Task ReportsAnUnknownUserAsNull()
    {
        Assert.Null(await _client.GetUserNameAsync("9999"));
    }

    [Fact]
    public async Task ReportsAnErrorStatusAsUnavailable()
    {
        await Assert.ThrowsAsync<JsonPlaceholderUnavailableException>(() => _client.GetUserNameAsync("500"));
    }

    private sealed class StubJsonPlaceholderHandler : HttpMessageHandler
    {
        private readonly Dictionary<string, (HttpStatusCode Status, string Body)> _responses = new();

        public StubJsonPlaceholderHandler Returns(string path, HttpStatusCode status, string body)
        {
            _responses[path] = (status, body);
            return this;
        }

        protected override Task<HttpResponseMessage> SendAsync(HttpRequestMessage request, CancellationToken cancellationToken)
        {
            var path = request.RequestUri!.AbsolutePath;
            var (status, body) = _responses.TryGetValue(path, out var found) ? found : (HttpStatusCode.NotFound, "{}");
            return Task.FromResult(new HttpResponseMessage(status)
            {
                Content = new StringContent(body, Encoding.UTF8, "application/json")
            });
        }
    }
}
