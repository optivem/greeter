using SystemTests.Legacy.Mod05.Base;

namespace SystemTests.Legacy.Mod05.E2eTests;

public class GreetUserNegativeUiTest : GreetUserNegativeBaseTest
{
    protected override Task SetMyGreeterDriverAsync()
    {
        return SetUpMyGreeterUiDriverAsync();
    }
}
