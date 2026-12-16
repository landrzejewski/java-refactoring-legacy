import type { LoyaltyRepository } from './LoyaltyRepository.js';

export class LoyaltyService {
  constructor(private readonly repository: LoyaltyRepository) {}

  points(email: string): number {
    return this.repository.find(email);
  }
}
