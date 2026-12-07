using Driver.Port.External.JsonPlaceholder.Dtos;
using Common;
using Dsl.Core.Shared;

namespace Dsl.Core.External.JsonPlaceholder.UseCases.Base;

public class JsonPlaceholderUseCaseResult<TSuccessResponse, TSuccessVerification>
    : UseCaseResult<TSuccessResponse, JsonPlaceholderErrorResponse, TSuccessVerification, ErrorVerification<JsonPlaceholderErrorResponse>>
    where TSuccessVerification : ResponseVerification<TSuccessResponse>
{
    public JsonPlaceholderUseCaseResult(
        Result<TSuccessResponse, JsonPlaceholderErrorResponse> result,
        UseCaseContext context,
        Func<TSuccessResponse, UseCaseContext, TSuccessVerification> verificationFactory)
        : base(result, context, verificationFactory, (error, ctx) => new ErrorVerification<JsonPlaceholderErrorResponse>(error, ctx, e => e.Message))
    {
    }
}
