# waits until Codex usage resets (22:31), then reruns the interrupted jobs
while [ "$(date +%H%M)" -lt 2235 ]; do sleep 60; done
bash "$(dirname "$0")/queue.sh" labback2:lab-back quizreact2:quiz-react haptics2:haptics
