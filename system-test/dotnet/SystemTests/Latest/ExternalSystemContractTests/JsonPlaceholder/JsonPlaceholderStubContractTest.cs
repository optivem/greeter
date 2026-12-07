using Dsl.Port;

namespace SystemTests.Latest.ExternalSystemContractTests.JsonPlaceholder;

public class JsonPlaceholderStubContractTest : BaseJsonPlaceholderContractTest
{
    protected override ExternalSystemMode? FixedExternalSystemMode => ExternalSystemMode.Stub;
}
