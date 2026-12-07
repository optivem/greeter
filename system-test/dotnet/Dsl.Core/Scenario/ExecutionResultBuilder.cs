using Dsl.Core.Shared;
using Common;
using Dsl.Core.UseCase.UseCases.Base;
using Driver.Port.Dtos.Error;

namespace Dsl.Core.Scenario
{
    public class ExecutionResultBuilder<TSuccessResponse, TSuccessVerification>
        where TSuccessVerification : ResponseVerification<TSuccessResponse>
    {
        private readonly MyGreeterUseCaseResult<TSuccessResponse, TSuccessVerification> _result;
        private string? _userId;

        internal ExecutionResultBuilder(UseCaseResult<TSuccessResponse, SystemError, TSuccessVerification, SystemErrorFailureVerification> result)
        {
            // Cast to derived type - the result is always a MyGreeterUseCaseResult at runtime
            _result = (MyGreeterUseCaseResult<TSuccessResponse, TSuccessVerification>)result;
        }

        public ExecutionResultBuilder<TSuccessResponse, TSuccessVerification> UserId(string? userId)
        {
            _userId = userId;
            return this;
        }

        public ExecutionResult<TSuccessResponse, TSuccessVerification> Build()
        {
            return new ExecutionResult<TSuccessResponse, TSuccessVerification>(_result, _userId);
        }
    }
}
