# Contributing

Run `bash verify.sh` before proposing changes. Include a minimal reproducer for each behavioral fix. Update [test/Checks.java](test/Checks.java) and describe the effect on memory use and running time.

The caller sets a strict watermark and a finite pattern length. All matching subsequences are reported. Partial matches can grow combinatorially and event IDs are retained for deduplication.
