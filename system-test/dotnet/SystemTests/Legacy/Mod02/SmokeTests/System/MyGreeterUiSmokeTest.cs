using SystemTests.Legacy.Mod02.Base;
using Xunit;

namespace SystemTests.Legacy.Mod02.SmokeTests.System;

public class MyGreeterUiSmokeTest : BaseRawTest
{
    public override async Task InitializeAsync()
    {
        await base.InitializeAsync();
        await SetUpMyGreeterBrowserAsync();
    }

    [Fact]
    public async Task ShouldBeAbleToGoToMyGreeter()
    {
        var response = await myGreeterUiPage!.GotoAsync(_configuration.MyGreeterUiBaseUrl);

        Assert.Equal(200, response!.Status);


        var contentType = response.Headers["content-type"];
        Assert.NotNull(contentType);
        Assert.Contains("text/html", contentType);

        var pageContent = await myGreeterUiPage.ContentAsync();
        Assert.Contains("<html", pageContent);
        Assert.Contains("</html>", pageContent);
    }
}











