using System.Diagnostics.CodeAnalysis;

namespace Driver.Port.Dtos;

[SuppressMessage("Major Code Smell", "S2094:Classes should not be empty",
    Justification = "The driver port's baseline contract: every operation takes a request and returns a response, even without data.")]
public class GoToMyGreeterResponse
{
}
