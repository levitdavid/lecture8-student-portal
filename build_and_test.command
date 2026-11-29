#!/bin/bash
# Сборка, тесты и отчёт о покрытии (JaCoCo)
cd "$(dirname "$0")"
mkdir -p logs
export JAVA_HOME=$(/usr/libexec/java_home -v 25)
chmod +x mvnw
./mvnw -B clean verify 2>&1 | tee logs/build.log
STATUS=${PIPESTATUS[0]}
CSV=target/site/jacoco/jacoco.csv
if [ -f "$CSV" ]; then
  echo ""
  echo "================ ПОКРЫТИЕ ТЕСТАМИ (JaCoCo) ================"
  awk -F, 'NR>1 { im+=$4; ic+=$5; lm+=$8; lc+=$9; bm+=$6; bc+=$7 }
    END { printf "  Инструкции: %6.2f%%  (%d из %d)\n", 100*ic/(im+ic), ic, im+ic;
          printf "  Строки:     %6.2f%%  (%d из %d)\n", 100*lc/(lm+lc), lc, lm+lc;
          if (bm+bc>0) printf "  Ветвления:  %6.2f%%  (%d из %d)\n", 100*bc/(bm+bc), bc, bm+bc }' "$CSV" | tee -a logs/build.log
  echo "  Минимальный порог: 72%  ·  HTML-отчёт: target/site/jacoco/index.html" | tee -a logs/build.log
  echo "==========================================================="
fi
echo "== EXIT $STATUS ==" | tee -a logs/build.log
