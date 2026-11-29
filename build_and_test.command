#!/bin/bash
cd "$(dirname "$0")"
mkdir -p logs
export JAVA_HOME=$(/usr/libexec/java_home -v 25)
chmod +x mvnw
./mvnw -B clean verify 2>&1 | tee logs/build.log
STATUS=${PIPESTATUS[0]}
CSV=target/site/jacoco/jacoco.csv
if [ -f "$CSV" ]; then
  awk -F, 'NR>1 { im+=$4; ic+=$5; lm+=$8; lc+=$9 }
    END { printf "coverage: instructions %.2f%%, lines %.2f%%\n", 100*ic/(im+ic), 100*lc/(lm+lc) }' "$CSV" | tee -a logs/build.log
fi
echo "== EXIT $STATUS ==" | tee -a logs/build.log
