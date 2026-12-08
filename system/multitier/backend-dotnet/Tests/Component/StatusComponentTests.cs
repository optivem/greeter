using System.Net;
using Microsoft.AspNetCore.Mvc.Testing;
using Xunit;

namespace MyCompany.MyGreeter.Backend.Tests.Component;

/// <summary>
/// The public /api/status/{system} probes over HTTP: no token needed, exactly {"status":"UP"} (200) for the
/// backend, 404 for an unknown system.
/// </summary>
public class StatusComponentTests : IClassFixture<MyGreeterWebApplicationFactory>
{
    private readonly MyGreeterWebApplicationFactory _factory;

    public StatusComponentTests(MyGreeterWebApplicationFactory factory) => _factory = factory;

    [Fact]
    public async Task BackendIsUpWhenTheDatabaseAnswers()
    {
        var response = await _factory.CreateClient().GetAsync("/api/status/backend");

        Assert.Equal(HttpStatusCode.OK, response.StatusCode);
        Assert.Equal("{\"status\":\"UP\"}", await response.Content.ReadAsStringAsync());
    }

    [Fact]
    public async Task UnknownSystemIsNotFound()
    {
        var response = await _factory.CreateClient().GetAsync("/api/status/nope");

        Assert.Equal(HttpStatusCode.NotFound, response.StatusCode);
    }
}
