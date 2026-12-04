def call() {
    sh '''
        set -eu

        echo "Deploying to inactive environment..."
        kubectl apply -f "$TARGET_MANIFEST"

        kubectl rollout status \
            "deployment/$TARGET_DEPLOYMENT" \
            --timeout=120s

        echo "Starting port-forward..."

        kubectl port-forward \
            "deployment/$TARGET_DEPLOYMENT" \
            18081:80 \
            > /tmp/blue-green-port-forward.log 2>&1 &

        PF_PID=$!

        trap 'kill "$PF_PID" 2>/dev/null || true' EXIT

        HEALTHY=false

        for (( i=1; i<=15; i++ )); do
            echo "Health check attempt: $i"

            if curl -fsS \
                --connect-timeout 2 \
                --max-time 5 \
                http://127.0.0.1:18081/ \
                -o /dev/null; then

                HEALTHY=true
                echo "SUCCESS: Target environment is healthy!"
                break
            fi

            echo "Connection failed. Retrying..."
            sleep 2
        done

        if [ "$HEALTHY" != "true" ]; then
            echo "ERROR: All 15 health checks failed!"

            echo "Port-forward logs:"
            cat /tmp/blue-green-port-forward.log

            exit 1
        fi

        echo "Health verification completed successfully."
    '''
}