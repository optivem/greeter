using Dsl.Core.Shared;
using Shouldly;
using Driver.Port.Dtos;

namespace Dsl.Core.UseCase.UseCases;

public class GreetVerification : ResponseVerification<GreetResponse>
{
    public GreetVerification(GreetResponse response, UseCaseContext context)
        : base(response, context)
    {
    }

    public GreetVerification Message(string expectedMessage)
    {
        Response.Message.ShouldBe(expectedMessage,
            $"Expected greeting to be '{expectedMessage}', but was '{Response.Message}'");
        return this;
    }
}
