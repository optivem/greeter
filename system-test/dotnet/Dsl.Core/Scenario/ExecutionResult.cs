using Dsl.Core.Shared;
using Common;
using Dsl.Core.UseCase.UseCases.Base;

namespace Dsl.Core.Scenario
{
    public class ExecutionResult<TSuccessResponse, TSuccessVerification>
        where TSuccessVerification : ResponseVerification<TSuccessResponse>
    {
        internal ExecutionResult(MyGreeterUseCaseResult<TSuccessResponse, TSuccessVerification> result, string? userId)
        {
            if (result == null)
            {
                throw new ArgumentException("Result cannot be null");
            }

            Result = result;
            UserId = userId;
        }

        public MyGreeterUseCaseResult<TSuccessResponse, TSuccessVerification> Result { get; }

        /// <summary>How long the When step took to run, for asserting that a failure was fast.</summary>
        public TimeSpan Elapsed { get; internal set; }

        /// <summary>The id of the user the executed operation was about.</summary>
        public string? UserId { get; }
    }
}
