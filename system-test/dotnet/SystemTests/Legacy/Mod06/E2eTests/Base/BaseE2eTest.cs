using Dsl.Port;
using Dsl.Core.Shared;
using SystemTests.Legacy.Mod06.Base;

namespace SystemTests.Legacy.Mod06.E2eTests.Base;

public abstract class BaseE2eTest : BaseChannelDriverTest
{
    protected override ExternalSystemMode? GetFixedExternalSystemMode()
    {
        return ExternalSystemMode.Real;
    }
}
