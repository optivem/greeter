namespace Dsl.Port.Assume;

using Dsl.Port.Assume.Steps;

public interface IAssumeStage
{
    IAssumeRunning MyGreeter();

    IAssumeRunning JsonPlaceholder();
}
