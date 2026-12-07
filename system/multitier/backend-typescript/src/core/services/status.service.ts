import { Injectable } from '@nestjs/common';
import { DataSource } from 'typeorm';

export const STATUS_SYSTEMS = ['backend'] as const;
export type StatusSystem = (typeof STATUS_SYSTEMS)[number];

/** Answers "is this part of the system up?" for the frontend's wake-up screen. Any failure is DOWN, never an exception. */
@Injectable()
export class StatusService {
  constructor(private readonly dataSource: DataSource) {}

  async isUp(system: StatusSystem): Promise<boolean> {
    switch (system) {
      case 'backend':
        return this.databaseAnswers();
    }
  }

  private async databaseAnswers(): Promise<boolean> {
    try {
      await this.dataSource.query('SELECT 1');
      return true;
    } catch {
      return false;
    }
  }
}
