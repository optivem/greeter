using Driver.Port.External.JsonPlaceholder.Dtos;
using Dsl.Core.Shared;
using Shouldly;

namespace Dsl.Core.External.JsonPlaceholder.UseCases;

public class GetUserVerification : ResponseVerification<GetUserResponse>
{
    public GetUserVerification(GetUserResponse response, UseCaseContext context)
        : base(response, context)
    {
    }

    public GetUserVerification UserId(string expectedUserId)
    {
        Response.UserId.ShouldBe(expectedUserId,
            $"Expected user id to be '{expectedUserId}', but was '{Response.UserId}'");
        return this;
    }

    public GetUserVerification Name(string expectedName)
    {
        Response.Name.ShouldBe(expectedName,
            $"Expected user name to be '{expectedName}', but was '{Response.Name}'");
        return this;
    }
}
