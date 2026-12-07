namespace Dsl.Port.Assume;

using Dsl.Port.Assume.Steps;

public interface IAssumeStage
{
    IAssumeRunning MyGreeter();

    IAssumeRunning Erp();

    IAssumeRunning Tax();

    IAssumeRunning Clock();

    IAssumeRunning IdentityProvider();
}
