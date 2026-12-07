using Dsl.Port;

namespace SystemTests.Latest.ExternalSystemContractTests.JsonPlaceholder;

public class JsonPlaceholderRealContractTest : BaseJsonPlaceholderContractTest
{
    protected override ExternalSystemMode? FixedExternalSystemMode => ExternalSystemMode.Real;
}
