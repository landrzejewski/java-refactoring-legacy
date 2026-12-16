import { readFileSync } from 'node:fs';
import { fileURLToPath } from 'node:url';

import { describe } from 'vitest';

import { Scene } from '../../support/scene.js';
import { runS06Script } from './S06Script.js';
import * as start from './start/Driver.js';
import * as step1 from './step1/Driver.js';
import * as step2 from './step2/Driver.js';
import * as step3 from './step3/Driver.js';
import * as step4 from './step4/Driver.js';

// Zatwierdzony wynik jest wspólny z Javą i z golden master starego systemu.
const APPROVED = fileURLToPath(
  new URL('../../../../../src/test/resources/workshop/cinema-manager.approved.txt', import.meta.url),
);

/** Każdy krok podziału monolitu daje dokładnie ten sam zapis dnia co stary system. */
describe('S06GoldenMasterTest', () => {
  describe('everyStepKeepsTheApprovedBehaviour', () => {
    Scene.variants<string, string>()
      .variant('start', () => runS06Script(new start.Driver()))
      .variant('step1', () => runS06Script(new step1.Driver()))
      .variant('step2', () => runS06Script(new step2.Driver()))
      .variant('step3', () => runS06Script(new step3.Driver()))
      .variant('step4', () => runS06Script(new step4.Driver()))
      .expect('jeden dzień kina', '2026-03-09/10', readFileSync(APPROVED, 'utf8').replaceAll('\r\n', '\n'))
      .tests();
  });
});
