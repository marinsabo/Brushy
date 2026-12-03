# usage: run.sh <lane> <branch>
L=$1; B=$2; SP=${LANES_DIR:-$(cd "$(dirname "$0")" && pwd)}; MODEL=${3:-}
W=/home/marin/dev/Personal/Brushy-$B
cd /home/marin/dev/Personal/Brushy && { [ -d $W ] || git worktree add -q -b $B $W main; }
codex exec ${MODEL:+-m "$MODEL"} --cd $W -s workspace-write -c 'sandbox_workspace_write.network_access=true' -c 'sandbox_workspace_write.writable_roots=["/home/marin/.gradle","/home/marin/.android","/home/marin/.brushy-toolchain","/home/marin/.local/share/kotlin","/tmp"]' -o $SP/$L.report.md - < $SP/$L.md > $SP/$L.log 2>&1
echo "exit $?"; wc -c $SP/$L.report.md; tail -c 300 $SP/$L.log
