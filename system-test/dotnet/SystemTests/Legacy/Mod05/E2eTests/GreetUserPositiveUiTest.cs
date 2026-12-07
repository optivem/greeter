using SystemTests.Legacy.Mod05.Base;

namespace SystemTests.Legacy.Mod05.E2eTests;

public class GreetUserPositiveUiTest : GreetUserPositiveBaseTest
{
    protected override Task SetMyGreeterDriverAsync()
    {
        return SetUpMyGreeterUiDriverAsync();
    }
}
