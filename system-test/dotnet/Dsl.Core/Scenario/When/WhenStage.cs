// optivem-sample:begin
using Dsl.Core.Scenario.When.Steps;
// optivem-sample:end
using Dsl.Port.When;
// optivem-sample:begin
using Dsl.Port.When.Steps;
// optivem-sample:end
using Optivem.Testing;

namespace Dsl.Core.Scenario.When
{
    public class WhenStage : BaseClause, IWhenStage
    {
        // optivem-sample:begin
        private readonly UseCaseDsl _app;
        private readonly ScenarioDsl _scenario;
        private readonly DefaultGivens _defaults;
        private readonly Func<Task>? _givenSetup;
        // optivem-sample:end

        public WhenStage(Channel? channel, UseCaseDsl app, ScenarioDsl scenario, DefaultGivens defaults, Func<Task>? givenSetup = null)
            : base(channel)
        {
            // optivem-sample:begin
            _app = app;
            _scenario = scenario;
            _defaults = defaults;
            _givenSetup = givenSetup;
            // optivem-sample:end
        }

        public WhenStage(Channel? channel, UseCaseDsl app, ScenarioDsl scenario)
            : this(channel, app, scenario, new DefaultGivens(app), null)
        {
        }

        // optivem-sample:begin
        private async Task EnsureGiven()
        {
            if (_givenSetup != null)
            {
                await _givenSetup();
            }

            await _defaults.EnsureAsync(whenStepRuns: true);
        }

        public WhenGreet Greet()
        {
            return new WhenGreet(_app, _scenario, () => EnsureGiven());
        }

        IWhenGreet IWhenStage.Greet() => Greet();
        // optivem-sample:end
    }
}
