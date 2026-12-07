import type { GivenStage } from '../given-stage.js';
import type { WhenStage } from '../../when/when-stage.js';
import type { ThenStage } from '../../then/then-stage.js';

export interface GivenProfile {
  withFirstName(firstName: string): GivenProfile;
  withLastName(lastName: string): GivenProfile;
  withStreet(street: string): GivenProfile;
  withPostalCode(postalCode: string): GivenProfile;
  withCity(city: string): GivenProfile;
  withCountry(country: string): GivenProfile;  and(): GivenStage;
  when(): WhenStage;
  then(): ThenStage;
}
