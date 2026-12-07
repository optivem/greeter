namespace SystemTests.Legacy.Mod05.SmokeTests.System;

public class MyGreeterUiSmokeTest : MyGreeterBaseSmokeTest
{
    protected override async Task SetUpMyGreeterDriverAsync()
    {
        await SetUpMyGreeterUiDriverAsync();
    }
}









