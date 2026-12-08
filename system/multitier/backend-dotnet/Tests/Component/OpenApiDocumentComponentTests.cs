using System.Net;
using System.Text.Json;
using Microsoft.AspNetCore.Mvc.Testing;
using Microsoft.Extensions.Configuration;
using Xunit;

namespace MyCompany.MyGreeter.Backend.Tests.Component;

/// <summary>The generated OpenAPI document is served at springdoc's URL and describes the API's endpoints.</summary>
public class OpenApiDocumentComponentTests : IClassFixture<MyGreeterWebApplicationFactory>
{
    private readonly MyGreeterWebApplicationFactory _factory;

    public OpenApiDocumentComponentTests(MyGreeterWebApplicationFactory factory) => _factory = factory;

    /// <summary>MapMyGreeterOpenApi maps nothing under the prod profile (B-PRG 4.4).</summary>
    [Fact]
    public void OnlyAppProfileProdTurnsTheDocsOff()
    {
        static IConfiguration Config(string? profile) =>
            new ConfigurationBuilder()
                .AddInMemoryCollection(new Dictionary<string, string?> { ["APP_PROFILE"] = profile })
                .Build();

        Assert.True(Api.ProductionConfigGuard.IsProdProfile(Config("prod")));
        Assert.False(Api.ProductionConfigGuard.IsProdProfile(Config("dev")));
        Assert.False(Api.ProductionConfigGuard.IsProdProfile(Config(null)));
    }

    [Fact]
    public async Task OpenApiDocumentDescribesTheApi()
    {
        var client = _factory.CreateClient(new WebApplicationFactoryClientOptions { AllowAutoRedirect = false });

        var response = await client.GetAsync("/v3/api-docs");

        Assert.Equal(HttpStatusCode.OK, response.StatusCode);
        using var document = JsonDocument.Parse(await response.Content.ReadAsStringAsync());
        Assert.Equal("MyGreeter API", document.RootElement.GetProperty("info").GetProperty("title").GetString());
        var paths = document.RootElement.GetProperty("paths");
        Assert.True(paths.TryGetProperty("/api/greetings/{userId}", out _), "Expected the OpenAPI document to describe /api/greetings/{userId}");
    }
}
