while [ "$(date +%H%M)" -lt 2240 ]; do sleep 60; done
bash "$(dirname "$0")/queue.sh" shopprice:shop-price
