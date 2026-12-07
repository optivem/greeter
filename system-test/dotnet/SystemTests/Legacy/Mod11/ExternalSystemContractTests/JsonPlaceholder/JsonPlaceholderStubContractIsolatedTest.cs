using Dsl.Port;
using SystemTests.Legacy.Mod11.ExternalSystemContractTests.Base;

namespace SystemTests.Legacy.Mod11.ExternalSystemContractTests.JsonPlaceholder;

[Collection("Isolated")]
[Trait("Category", "isolated")]
public class JsonPlaceholderStubContractIsolatedTest : BaseExternalSystemContractTest
{
    protected override ExternalSystemMode? FixedExternalSystemMode => ExternalSystemMode.Stub;

    [Fact]
    public async Task ShouldBeUnavailableWhenConfiguredUnavailable()
    {
        await Scenario()
            .Given().JsonPlaceholder().Unavailable()
            .Then().JsonPlaceholder().IsUnavailable();
    }
}
