namespace SystemTests.Legacy.Mod05.SmokeTests.System;

public class MyGreeterApiSmokeTest : MyGreeterBaseSmokeTest
{
    protected override Task SetUpMyGreeterDriverAsync()
    {
        SetUpMyGreeterApiDriver();
        return Task.CompletedTask;
    }
}









