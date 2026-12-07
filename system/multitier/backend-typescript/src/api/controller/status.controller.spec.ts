import type { INestApplication } from '@nestjs/common';
import { Test } from '@nestjs/testing';
import type * as http from 'http';
import request from 'supertest';
import { DataSource } from 'typeorm';
import { StatusService } from '../../core/services/status.service';
import { StatusController } from './status.controller';

describe('StatusController', () => {
  let app: INestApplication;
  let dbUp = true;

  beforeEach(async () => {
    dbUp = true;
    const moduleRef = await Test.createTestingModule({
      controllers: [StatusController],
      providers: [
        StatusService,
        {
          provide: DataSource,
          useValue: {
            query: () =>
              dbUp ? Promise.resolve([]) : Promise.reject(new Error('down')),
          },
        },
      ],
    }).compile();
    app = moduleRef.createNestApplication();
    await app.init();
  });

  afterEach(async () => {
    await app.close();
  });

  const get = (system: string) =>
    request(app.getHttpServer() as http.Server).get(`/api/status/${system}`);

  it('backend is UP when the database answers', async () => {
    const response = await get('backend');
    expect(response.status).toBe(200);
    expect(response.body).toEqual({ status: 'UP' });
  });

  it('backend is DOWN when the database fails', async () => {
    dbUp = false;
    const response = await get('backend');
    expect(response.status).toBe(503);
    expect(response.body).toEqual({ status: 'DOWN' });
  });

  it('an unknown system is not found', async () => {
    const response = await get('nope');
    expect(response.status).toBe(404);
  });
});
