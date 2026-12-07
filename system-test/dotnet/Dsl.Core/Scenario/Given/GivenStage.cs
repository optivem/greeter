using Dsl.Core.Scenario.When;
using Dsl.Core.Scenario.Then;
using Dsl.Port.Given;
using Dsl.Port.Given.Steps;
using Dsl.Port.Then;
using Dsl.Port.When;
using Optivem.Testing;

namespace Dsl.Core.Scenario.Given
{
    public class GivenStage : BaseClause, IGivenStage
    {
        private readonly UseCaseDsl _app;
        private readonly ScenarioDsl _scenario;
        private readonly List<GivenUser> _users = [];
        private readonly DefaultGivens _defaults;
        private GivenJsonPlaceholder? _jsonPlaceholder;

        public GivenStage(Channel? channel, UseCaseDsl app, ScenarioDsl scenario)
            : base(channel)
        {
            _app = app;
            _scenario = scenario;
            _defaults = new DefaultGivens(app);
        }

        public GivenUser User()
        {
            _defaults.MarkUser();
            var user = new GivenUser(this);
            _users.Add(user);
            return user;
        }

        IGivenUser IGivenStage.User() => User();

        public GivenJsonPlaceholder JsonPlaceholder()
        {
            _jsonPlaceholder = new GivenJsonPlaceholder(this);
            return _jsonPlaceholder;
        }

        IGivenJsonPlaceholder IGivenStage.JsonPlaceholder() => JsonPlaceholder();

        public WhenStage When()
        {
            return new WhenStage(Channel, _app, _scenario, _defaults, SetupGiven);
        }

        IWhenStage IGivenStage.When() => When();

        public ThenStageBase Then()
        {
            return new ThenStageBase(_app, SetupGiven);
        }

        IThenStage IGivenStage.Then() => Then();

        private async Task SetupGiven()
        {
            foreach (var user in _users)
            {
                await user.Execute(_app);
            }

            if (_jsonPlaceholder != null)
            {
                await _jsonPlaceholder.Execute(_app);
            }
        }
    }
}
