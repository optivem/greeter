import type { TestDetails } from '@playwright/test';

// Links a test to the use-case acceptance criteria it covers (for example
// UC-NNN.M, see docs/shared/specs/use-cases/). Each ID becomes a `tag` annotation, which
// Playwright's JUnit reporter writes into the <testcase> as
// <property name="tag" value="UC-NNN.M"/>: the same shape the Java build emits
// for @Tag("UC-NNN.M"), and what the `gh optivem spec` gate reads.
// Each ID is also a native Playwright tag (@UC-NNN.M), so `--grep` can select
// a use case's tests: `gh optivem system-test run --use-case UC-NNN` relies on it.
export function criteria(...ids: string[]): TestDetails {
    return {
        tag: ids.map((id) => `@${id}`),
        annotation: ids.map((id) => ({ type: 'tag', description: id })),
    };
}
