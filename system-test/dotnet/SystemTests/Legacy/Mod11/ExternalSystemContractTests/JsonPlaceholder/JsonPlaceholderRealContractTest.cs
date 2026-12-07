using Dsl.Port;

namespace SystemTests.Legacy.Mod11.ExternalSystemContractTests.JsonPlaceholder;

public class JsonPlaceholderRealContractTest : BaseJsonPlaceholderContractTest
{
    protected override ExternalSystemMode? FixedExternalSystemMode => ExternalSystemMode.Real;
}
