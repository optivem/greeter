using Dsl.Port.When.Steps.Base;

namespace Dsl.Port.When.Steps;

public interface IWhenGreet : IWhenStep
{
    IWhenGreet WithUserId(string? userId);
}
