using SystemTests.Legacy.Mod11.ExternalSystemContractTests.Base;

namespace SystemTests.Legacy.Mod11.ExternalSystemContractTests.JsonPlaceholder;

public abstract class BaseJsonPlaceholderContractTest : BaseExternalSystemContractTest
{
    [Fact]
    public async Task ShouldBeAbleToGetUser()
    {
        await Scenario()
            .Given().User().WithId("1").WithName("Leanne Graham")
            .Then().User("1").HasUserId("1").HasName("Leanne Graham");
    }
}
