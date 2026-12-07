using Dsl.Port;
using SystemTests.Latest.ExternalSystemContractTests.Base;

namespace SystemTests.Latest.ExternalSystemContractTests.JsonPlaceholder;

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
