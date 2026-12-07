using Dsl.Port;
using Dsl.Core.Shared;
using SystemTests.Legacy.Mod04.Base;

namespace SystemTests.Legacy.Mod04.E2eTests.Base;

public abstract class BaseE2eTest : BaseClientTest
{
    protected override ExternalSystemMode? GetFixedExternalSystemMode()
    {
        return ExternalSystemMode.Real;
    }

    public override async Task InitializeAsync()
    {
        await base.InitializeAsync();
        await SetMyGreeterClientAsync();
        SetUpExternalClients();
    }

    protected abstract Task SetMyGreeterClientAsync();
}
