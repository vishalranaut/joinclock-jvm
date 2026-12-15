# Event matching

## Goal

Detect overlapping event patterns despite out-of-order delivery.

## Decision

Feed out-of-order events to a priority queue sorted by event time and ID. A monotonic watermark releases ready events to a keyed subsequence automaton. Expire incomplete matches by their start time, preserve overlapping prefixes, and emit each unique sequence of IDs once.

## Constraints

The caller sets a strict watermark and a finite pattern length. All matching subsequences are reported. Partial matches can grow combinatorially and event IDs are retained for deduplication.

## Verification

Compare event-time matches with a subsequence enumeration over small generated inputs. Test overlapping matches and late arrivals. Run [the checks](../test/Checks.java) with `bash verify.sh`. The optional `bash benchmark.sh` measures the full verification cycle, including tool startup and compilation where applicable.
