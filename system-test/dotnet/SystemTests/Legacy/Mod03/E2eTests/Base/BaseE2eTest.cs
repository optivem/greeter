using Dsl.Port;
using Dsl.Core.Shared;
using SystemTests.Legacy.Mod03.Base;

namespace SystemTests.Legacy.Mod03.E2eTests.Base;

public abstract class BaseE2eTest : BaseRawTest
{
    protected override ExternalSystemMode? GetFixedExternalSystemMode()
    {
        return ExternalSystemMode.Real;
    }

    public override async Task InitializeAsync()
    {
        await base.InitializeAsync();
        await SetMyGreeterRawAsync();
        SetUpExternalHttpClients();
    }

    protected abstract Task SetMyGreeterRawAsync();
}
