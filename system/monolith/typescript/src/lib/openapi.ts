// Code-first OpenAPI, the Next.js twin of the Java backends' springdoc setup (OpenApiConfig). openapi.spec.ts fails
// when a route under src/app/api is missing here (or listed here but gone). Served at springdoc's URL, /v3/api-docs.

type Schema = Record<string, unknown>;

const problemDetail: Schema = {
  type: 'object',
  properties: {
    type: { type: 'string' },
    title: { type: 'string' },
    status: { type: 'integer' },
    detail: { type: 'string' },
    instance: { type: 'string' },
    timestamp: { type: 'string' },
    traceId: { type: 'string' },
    errors: {
      type: 'array',
      items: {
        type: 'object',
        properties: { field: { type: 'string' }, message: { type: 'string' }, code: { type: 'string' } },
      },
    },
  },
};

const greetingResponse: Schema = {
  type: 'object',
  properties: { message: { type: 'string' } },
  required: ['message'],
};

const json = (schema: Schema) => ({ content: { 'application/json': { schema } } });
const problem = (description: string) => ({
  description,
  content: { 'application/problem+json': { schema: { $ref: '#/components/schemas/ProblemDetail' } } },
});
const pathParam = (name: string) => ({ name, in: 'path', required: true, schema: { type: 'string' } });

const JSONPLACEHOLDER_UNAVAILABLE = {
  ...problem('JSONPlaceholder is unavailable; retry after the Retry-After header (seconds)'),
  headers: { 'Retry-After': { schema: { type: 'integer' } } },
};

interface Operation {
  summary: string;
  parameters?: unknown[];
  requestBody?: Schema;
  responses: Record<string, unknown>;
}

/** Every API route and method; keep in step with src/app/api (openapi.spec.ts checks it). */
export const API_OPERATIONS: Record<string, Partial<Record<'get' | 'post' | 'put', Operation>>> = {
  '/api/greetings/{userId}': {
    get: {
      summary: 'Greet a user by the name JSONPlaceholder has for the id',
      parameters: [pathParam('userId')],
      responses: {
        '200': { description: 'The greeting', ...json(greetingResponse) },
        '404': problem('JSONPlaceholder has no user with that id'),
        '422': problem('The user id is not a positive integer'),
        '503': JSONPLACEHOLDER_UNAVAILABLE,
      },
    },
  },
};

export function buildOpenApiDocument(): Schema {
  const paths = API_OPERATIONS;
  return {
    openapi: '3.1.0',
    info: { title: 'MyGreeter API', description: 'REST API for the MyGreeter backend', version: '1.0.0' },
    paths,
    components: {
      schemas: { ProblemDetail: problemDetail },
    },
  };
}
