using SystemTests.Latest.AcceptanceTests.Base;
using Optivem.Testing;
using Xunit;

namespace SystemTests.Latest.AcceptanceTests;

[Collection("Isolated")]
[Trait("Category", "isolated")]
public class GreetUserNegativeIsolatedTest : BaseAcceptanceTest
{
    private const string JsonPlaceholderUnavailable = "User information can't be retrieved right now";
    // A down JSONPlaceholder answers at once, so only the retry backoff (well under a second) delays the 503.
    private const int JsonPlaceholderDownFailFastSeconds = 5;
    // A slow JSONPlaceholder costs up to 3 attempts x 2s timeout plus backoff; the stub would take 20s.
    private const int JsonPlaceholderSlowFailFastSeconds = 12;

    [Trait("tag", "UC-001.5")]
    [Theory]
    [Isolated("takes the shared JSONPlaceholder stub down; parallel runs would find it failing")]
    [ChannelData(ChannelType.UI, ChannelType.API)]
    public async Task ShouldRejectGreetingWhenJsonPlaceholderIsUnavailable(Channel channel)
    {
        await Scenario(channel)
            .Given().JsonPlaceholder().Unavailable()
            .When().Greet()
            .Then().ShouldFail()
            .ErrorMessage(JsonPlaceholderUnavailable);
    }

    // Resilience: the system fails fast with 503 + Retry-After instead of hanging or guessing a name.
    // API only, because the assertions are about the HTTP response.
    [Trait("tag", "UC-001.5")]
    [Theory]
    [Isolated("takes the shared JSONPlaceholder stub down; parallel runs would find it failing")]
    [ChannelData(ChannelType.API)]
    public async Task ShouldFailFastWithServiceUnavailableWhenJsonPlaceholderIsDown(Channel channel)
    {
        await Scenario(channel)
            .Given().JsonPlaceholder().Unavailable()
            .When().Greet()
            .Then().ShouldFail()
            .ErrorMessage(JsonPlaceholderUnavailable)
            .ServiceUnavailable()
            .FailedWithinSeconds(JsonPlaceholderDownFailFastSeconds);
    }

    // The slow JSONPlaceholder answers only after 20s, far past the 2s outbound timeout: the call must give up on
    // its own (timeout times retries) well before JSONPlaceholder would have answered.
    [Trait("tag", "UC-001.6")]
    [Theory]
    [Isolated("makes the shared JSONPlaceholder stub slow; parallel runs would find it slow")]
    [ChannelData(ChannelType.API)]
    public async Task ShouldFailFastWithServiceUnavailableWhenJsonPlaceholderIsSlow(Channel channel)
    {
        await Scenario(channel)
            .Given().JsonPlaceholder().Slow()
            .When().Greet()
            .Then().ShouldFail()
            .ErrorMessage(JsonPlaceholderUnavailable)
            .ServiceUnavailable()
            .FailedWithinSeconds(JsonPlaceholderSlowFailFastSeconds);
    }
}
