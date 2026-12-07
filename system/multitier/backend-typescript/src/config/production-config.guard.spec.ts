import {
  ensureSafeForProduction,
  isProdProfile,
  productionConfigProblems,
} from './production-config.guard';

describe('production config guard', () => {
  it('treats only APP_PROFILE=prod as the prod profile', () => {
    expect(isProdProfile({ APP_PROFILE: 'prod' })).toBe(true);
    expect(isProdProfile({ APP_PROFILE: 'dev' })).toBe(false);
    expect(isProdProfile({})).toBe(false);
  });

  it('rejects the stub clock but accepts real mode', () => {
    expect(
      productionConfigProblems({ EXTERNAL_SYSTEM_MODE: 'stub' }),
    ).toContain(
      'EXTERNAL_SYSTEM_MODE is not real (prod reads the local clock; the stub clock is for test and pipeline stacks)',
    );
    expect(
      productionConfigProblems({ EXTERNAL_SYSTEM_MODE: 'real' }).some(
        (problem) => problem.startsWith('EXTERNAL_SYSTEM_MODE'),
      ),
    ).toBe(false);
  });

  it('accepts real values', () => {
    expect(
      productionConfigProblems({
        POSTGRES_DB_PASSWORD: 's3cret',
      }),
    ).toEqual([]);
  });

  it('rejects test defaults and missing values', () => {
    expect(
      productionConfigProblems({
        POSTGRES_DB_PASSWORD: 'app',
      }),
    ).toEqual(['POSTGRES_DB_PASSWORD is missing or the test default']);
    expect(productionConfigProblems({})).toHaveLength(1);
  });

  it('only checks under the prod profile', () => {
    expect(() => ensureSafeForProduction({})).not.toThrow();
    expect(() => ensureSafeForProduction({ APP_PROFILE: 'prod' })).toThrow(
      'Refusing to start with the prod profile',
    );
  });
});
