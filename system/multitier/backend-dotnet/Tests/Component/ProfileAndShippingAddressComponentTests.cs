using Microsoft.Extensions.DependencyInjection.Extensions;
using Microsoft.EntityFrameworkCore.Infrastructure;
using System.Net;
using System.Text;
using System.Text.Json;
using Microsoft.AspNetCore.Mvc.Testing;
using Microsoft.EntityFrameworkCore;
using Microsoft.Extensions.DependencyInjection;
using MyCompany.MyGreeter.Backend.Data;
using Xunit;

namespace MyCompany.MyGreeter.Backend.Tests.Component;

/// <summary>
/// The HTTP half of the profile and of the shipping address on orders: the profile is the caller's own
/// (names and email from the token until one is saved), and invalid profile and address fields come back
/// as one validation problem listing every failing field under its camelCase JSON path.
/// </summary>
public class ProfileAndShippingAddressComponentTests : IClassFixture<WebApplicationFactory<Program>>
{
    private const string ValidationDetail = "The request contains one or more validation errors";
    private const string ValidProfile =
        "{\"firstName\":\"Ana\",\"lastName\":\"Novak\",\"street\":\"Main St 1\",\"postalCode\":\"10115\",\"city\":\"Berlin\",\"country\":\"DE\"}";

    private readonly WebApplicationFactory<Program> _factory;

    public ProfileAndShippingAddressComponentTests(WebApplicationFactory<Program> factory)
    {
        _factory = factory.WithWebHostBuilder(builder =>
        {
            builder.ConfigureServices(services =>
            {
                var descriptor = services.SingleOrDefault(
                    d => d.ServiceType == typeof(DbContextOptions<AppDbContext>));
                if (descriptor != null)
                    services.Remove(descriptor);
                services.RemoveAll<IDbContextOptionsConfiguration<AppDbContext>>();

                services.AddDbContext<AppDbContext>(options =>
                    options.UseInMemoryDatabase("ProfileAndShippingAddressTestDb"));
            });
        });
    }

    private async Task<HttpResponseMessage> Send(HttpMethod method, string path, string? body = null)
    {
        var request = new HttpRequestMessage(method, path);
        if (body != null)
            request.Content = new StringContent(body, Encoding.UTF8, "application/json");
        return await _factory.CreateClient().SendAsync(request);
    }

    private static async Task<JsonElement> Json(HttpResponseMessage response) =>
        JsonDocument.Parse(await response.Content.ReadAsStringAsync()).RootElement;

    private static Dictionary<string, string> FieldErrors(JsonElement problem) =>
        problem.GetProperty("errors").EnumerateArray()
            .ToDictionary(e => e.GetProperty("field").GetString()!, e => e.GetProperty("message").GetString()!);

    [Fact]
    public async Task UpdateProfile_SavesTheProfileAndAnswersWithIt()
    {
        var update = await Send(HttpMethod.Put, "/api/account/profile",
            "{\"firstName\":\" Ana \",\"lastName\":\"Novak\",\"street\":\"1 High St\",\"postalCode\":\"SW1A 1AA\",\"city\":\"London\",\"country\":\"GB\"}");

        Assert.Equal(HttpStatusCode.OK, update.StatusCode);
        var saved = await Json(update);
        Assert.Equal("Ana", saved.GetProperty("firstName").GetString());
        Assert.Equal(JsonValueKind.Null, saved.GetProperty("email").ValueKind);

        var viewed = await Json(await Send(HttpMethod.Get, "/api/account/profile"));
        Assert.Equal("1 High St", viewed.GetProperty("street").GetString());
        Assert.Equal("SW1A 1AA", viewed.GetProperty("postalCode").GetString());
        Assert.Equal("London", viewed.GetProperty("city").GetString());
        Assert.Equal("GB", viewed.GetProperty("country").GetString());
    }

    [Fact]
    public async Task UpdateProfile_ReportsEveryEmptyOrBlankField()
    {
        var response = await Send(HttpMethod.Put, "/api/account/profile",
            "{\"firstName\":null,\"lastName\":\"\",\"street\":\"   \",\"city\":\" \",\"country\":\"\"}");

        Assert.Equal(HttpStatusCode.UnprocessableEntity, response.StatusCode);
        var problem = await Json(response);
        Assert.Equal(ValidationDetail, problem.GetProperty("detail").GetString());
        Assert.Equal(new Dictionary<string, string>
        {
            ["firstName"] = "First name is required",
            ["lastName"] = "Last name is required",
            ["street"] = "Street is required",
            ["postalCode"] = "Postal code is required",
            ["city"] = "City is required",
            ["country"] = "Country is required",
        }, FieldErrors(problem));
    }

    [Theory]
    [InlineData("FR")]
    [InlineData("de")]
    public async Task UpdateProfile_RejectsAnUnsupportedCountry(string country)
    {
        var response = await Send(HttpMethod.Put, "/api/account/profile",
            ValidProfile.Replace("\"DE\"", $"\"{country}\""));

        Assert.Equal(HttpStatusCode.UnprocessableEntity, response.StatusCode);
        Assert.Equal(new Dictionary<string, string> { ["country"] = "Country must be US, DE or GB" },
            FieldErrors(await Json(response)));
    }

    [Fact]
    public async Task UpdateProfile_RejectedChangeLeavesTheSavedProfile()
    {
        await Send(HttpMethod.Put, "/api/account/profile", ValidProfile);

        var rejected = await Send(HttpMethod.Put, "/api/account/profile",
            ValidProfile.Replace("\"Main St 1\"", "\"\""));

        Assert.Equal(HttpStatusCode.UnprocessableEntity, rejected.StatusCode);
        var viewed = await Json(await Send(HttpMethod.Get, "/api/account/profile"));
        Assert.Equal("Main St 1", viewed.GetProperty("street").GetString());
    }

    [Fact]
    public async Task PlaceOrder_ReportsEveryEmptyShippingAddressFieldWithTheOtherFieldErrors()
    {
        var response = await Send(HttpMethod.Post, "/api/orders",
            "{\"sku\":\"BOOK-123\",\"quantity\":0,\"shippingAddress\":" +
            "{\"firstName\":\"\",\"lastName\":\" \",\"street\":null,\"postalCode\":\"\",\"city\":\"   \",\"country\":\"\"}}");

        Assert.Equal(HttpStatusCode.UnprocessableEntity, response.StatusCode);
        var problem = await Json(response);
        Assert.Equal(ValidationDetail, problem.GetProperty("detail").GetString());
        Assert.Equal(new Dictionary<string, string>
        {
            ["quantity"] = "Quantity must be positive",
            ["shippingAddress.firstName"] = "First name is required",
            ["shippingAddress.lastName"] = "Last name is required",
            ["shippingAddress.street"] = "Street is required",
            ["shippingAddress.postalCode"] = "Postal code is required",
            ["shippingAddress.city"] = "City is required",
            ["shippingAddress.country"] = "Country is required",
        }, FieldErrors(problem));
    }

    [Fact]
    public async Task PlaceOrder_WithoutShippingAddressStillRequiresTheCountry()
    {
        var response = await Send(HttpMethod.Post, "/api/orders",
            "{\"sku\":\"BOOK-123\",\"quantity\":1,\"country\":\"  \"}");

        Assert.Equal(HttpStatusCode.UnprocessableEntity, response.StatusCode);
        Assert.Equal(new Dictionary<string, string> { ["country"] = "Country must not be empty" },
            FieldErrors(await Json(response)));
    }
}
