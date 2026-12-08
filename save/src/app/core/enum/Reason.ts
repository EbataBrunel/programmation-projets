export enum Reason {
  JE_SUIS_INTERESSE = 'JE_SUIS_INTERESSE',
  JE_NE_SUIS_PLUS_INTERESSE = 'JE_NE_SUIS_PLUS_INTERESSE',
  JE_NE_SUIS_PLUS_DISPONIBLE = 'JE_NE_SUIS_PLUS_DISPONIBLE',
  JE_VAIS_PRENDRE_UNE_PAUSE = 'JE_VAIS_PRENDRE_UNE_PAUSE',
  ORGANISATION_N_EST_PAS_BONNE = 'ORGANISATION_N_EST_PAS_BONNE',
  AUTRES = 'AUTRES'
}

export const ReasonLabels: Record<Reason, string> = {
  [Reason.JE_SUIS_INTERESSE]: 'Je suis intéressé',
  [Reason.JE_NE_SUIS_PLUS_INTERESSE]: 'Je ne suis plus intéressé',
  [Reason.JE_NE_SUIS_PLUS_DISPONIBLE]: 'Je ne suis plus disponible',
  [Reason.JE_VAIS_PRENDRE_UNE_PAUSE]: 'Je vais prendre une pause',
  [Reason.ORGANISATION_N_EST_PAS_BONNE]: "L'organisation n'est pas bonne",
  [Reason.AUTRES]: 'Autres'
};
