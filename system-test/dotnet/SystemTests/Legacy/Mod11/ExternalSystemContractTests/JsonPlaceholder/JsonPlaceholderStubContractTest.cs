using Dsl.Port;

namespace SystemTests.Legacy.Mod11.ExternalSystemContractTests.JsonPlaceholder;

public class JsonPlaceholderStubContractTest : BaseJsonPlaceholderContractTest
{
    protected override ExternalSystemMode? FixedExternalSystemMode => ExternalSystemMode.Stub;
}
