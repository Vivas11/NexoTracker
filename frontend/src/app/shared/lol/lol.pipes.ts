import { Pipe, PipeTransform } from '@angular/core';
import { duration, positionName, queueName, tierName, timeAgo } from './format';

/** Seconds → `m:ss`. */
@Pipe({ name: 'duration' })
export class DurationPipe implements PipeTransform {
  transform(seconds: number): string {
    return duration(seconds);
  }
}

/** Queue id → Spanish name. */
@Pipe({ name: 'queueName' })
export class QueueNamePipe implements PipeTransform {
  transform(queueId: number | null | undefined, gameMode?: string | null): string {
    return queueName(queueId, gameMode);
  }
}

/** Epoch ms → `hace 15 min`. */
@Pipe({ name: 'timeAgo' })
export class TimeAgoPipe implements PipeTransform {
  transform(epochMs: number): string {
    return timeAgo(epochMs);
  }
}

/** Riot tier → Spanish name. */
@Pipe({ name: 'tierName' })
export class TierNamePipe implements PipeTransform {
  transform(tier: string | null | undefined): string {
    return tierName(tier);
  }
}

/** Riot position → Spanish name. */
@Pipe({ name: 'positionName' })
export class PositionNamePipe implements PipeTransform {
  transform(position: string | null | undefined): string {
    return positionName(position);
  }
}
