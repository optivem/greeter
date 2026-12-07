using System.Text.Json;
using SystemTests.Legacy.Mod03.E2eTests.Base;
using Shouldly;
using Xunit;

namespace SystemTests.Legacy.Mod03.E2eTests;

public class GreetUserPositiveUiTest : BaseE2eTest
{
    protected override async Task SetMyGreeterRawAsync()
    {
        await SetUpMyGreeterBrowserAsync();
    }

    [Fact]
    public async Task ShouldGreetUser()
    {
        var getUserRequest = new HttpRequestMessage(HttpMethod.Get, new Uri(_configuration.JsonPlaceholderBaseUrl + "/users/1"));
        var getUserResponse = await _jsonPlaceholderHttpClient!.SendAsync(getUserRequest);
        ((int)getUserResponse.StatusCode).ShouldBe(200);
        using var userDoc = JsonDocument.Parse(await getUserResponse.Content.ReadAsStringAsync());
        var name = userDoc.RootElement.GetProperty("name").GetString();

        await myGreeterUiPage!.GotoAsync(_configuration.MyGreeterUiBaseUrl);
        await myGreeterUiPage.Locator("[aria-label=\"User Id\"]").FillAsync("1");
        await myGreeterUiPage.Locator("[aria-label=\"Greet\"]").ClickAsync();

        var notification = myGreeterUiPage.Locator("[role='alert'].notification.success[data-notification-id]");
        await notification.WaitForAsync();

        (await notification.TextContentAsync()).ShouldBe($"Hello, {name}!");
    }
}
