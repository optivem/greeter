using SystemTests.Legacy.Mod05.Base;

namespace SystemTests.Legacy.Mod05.E2eTests;

public class GreetUserNegativeApiTest : GreetUserNegativeBaseTest
{
    protected override Task SetMyGreeterDriverAsync()
    {
        SetUpMyGreeterApiDriver();
        return Task.CompletedTask;
    }
}
