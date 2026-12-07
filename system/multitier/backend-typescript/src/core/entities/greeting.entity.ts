import { Column, Entity, PrimaryGeneratedColumn } from 'typeorm';

/** One greeting served: who was greeted (JSONPlaceholder user id and name) and when. */
@Entity('greetings')
export class Greeting {
  @PrimaryGeneratedColumn('identity')
  id!: number;

  @Column({ name: 'user_id', type: 'bigint', nullable: false })
  userId!: string;

  @Column({ name: 'user_name', type: 'varchar', length: 255, nullable: false })
  userName!: string;

  @Column({ name: 'greeted_at', type: 'timestamptz', nullable: false })
  greetedAt!: Date;
}
