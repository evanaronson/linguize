'use strict';
// CardSamples.kt: the checks of the card's and the popup's pictures.

const change = (kind, from, to, why, confidence, impact, more) => ({ kind, from, to, why, confidence, impact, ...more });
const TEXT = 'Ayer yo fui al cine con mis amigo';
const deletion = change('fix', 'yo ', '', 'Spanish leaves out the subject when the verb already says who.', 6, 2);
const fix = change('fix', 'amigo', 'amigos', 'Mis is plural, so the noun is too.', 10, 8);
const rewording = change('natural', 'cine', 'cinema', 'More common in what you usually write.', 4, 5);
const covering = change('natural', 'con mis amigo', 'con unos amigos', 'It hasn\'t been said which friends.', 8, 5);
const reviewed = (...changes) => ({ text: TEXT, changes });
const clean = { text: 'Bon dia' };

const REQUEST = 'Quiero que me envies el contrato.';
const accent = change('fix', 'envies', 'envíes', 'The accent keeps the í and e apart.', 9, 3);
const sender = { about: 'Who sends it?', assumed: 'You', words: 'me envies', alternatives: ['Your colleague', 'The agency'] };
const contract = { about: 'Which contract?', assumed: 'The rental one' };
const colleague = { about: 'Who sends it?', answer: 'Your colleague' };
const landing = {
  text: 'Quiero que me envíes el contrato.', overall: 'could_land_differently', summary: 'polite but cold', warmth: 2, directness: 4, formality: 3,
  drivers: ['Quiero que'], notes: ['Requests are often softened with podrías.', 'Usted would be safer with someone you haven\'t met.'],
};
const request = { text: REQUEST, changes: [accent], assumptions: [sender, contract], meaning: 'I want you to send me the contract.', landing };
const linked = { ...request, changes: [{ ...accent, assumes: [0] }] };
const { meaning } = request;

module.exports = { change, TEXT, deletion, fix, rewording, covering, reviewed, clean, REQUEST, accent, sender, contract, colleague, landing, request, linked, meaning };
