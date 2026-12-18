# The tara between relatives

Confirmed 2026-12-14: what each member of a family is to every other, by the tara between their janma nakshatras.

## Rule
1. Count the navatara (`navatara.md`) from one person's janma nakshatra to a relative's. The tara says what the relative is
   to that person.
2. It has a direction, so it is read both ways. A family of four gives 4 × 3 = 12 readings.
3. The manner holds between any two relatives. The last column is for a child of the family, as seen by a parent, brother or
   sister:

<!-- ConfirmedRelativesTaraTest reads this table. -->
| Tara of the relative | Manner | Tone | If the relative is a child |
|---|---|---|---|
| Janma | supportive, or very destructive | Mixed | said to be fatal to them unless the remedy is done, the eka nakshatra dosha puja |
| Sampat | a blessing | Supportive | brings blessings, always auspicious for them |
| Vipat | struggling | Difficult | constant strife, little peace, many obstacles |
| Kshema | caring | Supportive | gentle and caring, tends to feel lonely; brings prosperity and well-being |
| Pratyari | punishing | Difficult | the two are opposed to each other |
| Sadhaka | serving | Supportive | an achiever, and an able help to them |
| Vadha | exploiting | Difficult | may steal from them and fall into addictions |
| Mitra | loving | Supportive | dutiful and friendly, removes obstacles, dear to them |
| Atimitra | a blessing | Supportive | very dear to them, brings fame and well-being to the family |

4. The two directions always pair up: Janma with Janma, Sampat with Atimitra, Vipat with Mitra, Kshema with Vadha, Pratyari
   with Sadhaka. This follows from the count.
5. An extreme reading needs support from the birth charts before it is taken literally: the source names planets in the
   badhaka sign, its lord, and planets in the 8th sign of his Table 18. That 8th follows the Vriddha count and is often not the
   8th house: for a Cancer lagna it is Sagittarius.

## Sources
- Sanjay Rath, *Brihat Nakshatra* (ed. Chistabo, 2014), "Navatara relationships", pp. 42–45. The effects of a child are his
  list, after Garga; the manners are his five pairs. The ten counts he works out there are tests.

## Encoding
- `FamilyTaras` is the canonical result: the members and every ordered pair. `TaraRelation` is one reading, with codes for
  the manner, tone and effect (`Manner`, `Tone`, `ChildEffect`, which also hold the wording above). The table is in
  `RelativesTaraRules`.
- `GET /api/match/taras` in `jyotish-web` returns it as JSON with the source (`Citation`), and the family view shows both.
- **Our choices:** the tone is our label for the manner. The source's list is for a child and a parent or sibling; it is used
  for a child seen by any brother or sister, older or younger. A husband, wife or parent is described by the manner and by the
  tara's own meaning.

## Left unchanged
- **Scoring:** no score uses it.

## Not confirmed
- **The support asked for in rule 5** is not worked out, though the badhaka sign now is (`badhaka.md`): the code gives every reading and leaves the check to the reader.
- **Changes after marriage or in a dasha**, which the source mentions without a rule.
