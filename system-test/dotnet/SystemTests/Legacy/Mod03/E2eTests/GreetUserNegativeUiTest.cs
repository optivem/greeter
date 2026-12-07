using SystemTests.Legacy.Mod03.E2eTests.Base;
using Shouldly;
using Xunit;

namespace SystemTests.Legacy.Mod03.E2eTests;

public class GreetUserNegativeUiTest : BaseE2eTest
{
    protected override async Task SetMyGreeterRawAsync()
    {
        await SetUpMyGreeterBrowserAsync();
    }

    [Fact]
    public async Task ShouldRejectUserIdThatIsNotANumber()
    {
        await myGreeterUiPage!.GotoAsync(_configuration.MyGreeterUiBaseUrl);
        await myGreeterUiPage.Locator("[aria-label=\"User Id\"]").FillAsync("abc");
        await myGreeterUiPage.Locator("[aria-label=\"Greet\"]").ClickAsync();

        var notification = myGreeterUiPage.Locator("[role='alert'].notification.error[data-notification-id]");
        await notification.WaitForAsync();

        (await notification.Locator(".error-message").TextContentAsync())
            .ShouldBe("The request contains one or more validation errors");
        (await notification.Locator(".field-error").AllTextContentsAsync())
            .ShouldContain("userId: User id must be a positive integer");
    }
}
