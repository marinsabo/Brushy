# usage: queue.sh lane:branch ... ; starts each job when fewer than 3 Codex jobs run (RAM is tight)
for j in "$@"; do
  while [ "$(pgrep -f -c 'codex exec')" -ge 3 ]; do sleep 30; done
  bash "$(dirname "$0")/run.sh" "${j%%:*}" "${j##*:}" &
  sleep 60
done
wait
