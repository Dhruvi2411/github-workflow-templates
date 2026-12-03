def call() {
    def previous = env.ACTIVE_ENV
    def target = env.TARGET_ENV
    def firstDeployment = (env.FIRST_DEPLOYMENT == 'true')

    try {
        if (firstDeployment) {
            echo "First deployment detected!"
            echo "Creating Service for ${target}..."

            sh '''
                set -e
                kubectl apply -f blue-green-k8s/blue-deployment.yaml
                kubectl apply -f blue-green-k8s/green-deployment.yaml

                kubectl rollout status deployment/blue-deployment --timeout=120s
                kubectl rollout status deployment/green-deployment --timeout=120s

                kubectl apply -f blue-green-k8s/service.yaml
            '''
        }

        withEnv(["PATCH_ENV=${target}"]) {
            sh '''
                set -e

                echo "Switching traffic to $PATCH_ENV..."

                kubectl patch service shopping-service \
                    --type=merge \
                    -p '{"spec":{"selector":{"app":"shopping","environment":"'"$PATCH_ENV"'"}}}'

                echo "Checking Service selector..."
                kubectl get service shopping-service \
                    -o jsonpath='{.spec.selector}'
                echo ""

                echo "Waiting for ready Service endpoints..."

                READY=false

                for i in $(seq 1 15); do
                    ADDRESSES=$(kubectl get endpoints shopping-service \
                        -o jsonpath='{.subsets[*].addresses[*].ip}')

                    if [ -n "$ADDRESSES" ]; then
                        READY=true
                        echo "Ready endpoints: $ADDRESSES"
                        break
                    fi

                    echo "Endpoints not ready. Retrying..."
                    sleep 2
                done

                if [ "$READY" != "true" ]; then
                    echo "ERROR: No ready endpoints found!"
                    exit 1
                fi

                echo "Testing live application traffic..."

                HEALTHY=false

                for i in $(seq 1 10); do
                    if curl -fsS \
                        --connect-timeout 2 \
                        --max-time 5 \
                        "http://$(minikube ip):30080/" \
                        -o /dev/null; then

                        HEALTHY=true
                        echo "Application is responding!"
                        break
                    fi

                    echo "Health check failed. Retrying..."
                    sleep 2
                done

                if [ "$HEALTHY" != "true" ]; then
                    echo "ERROR: Live traffic verification failed!"
                    exit 1
                fi

                echo "SUCCESS: $PATCH_ENV is now active!"
            '''
        }

    } catch (err) {
        echo "Traffic switching or verification failed!"

        if (!firstDeployment && previous in ['blue', 'green']) {
            echo "Rolling back to ${previous}..."

            withEnv(["PATCH_ENV=${previous}"]) {
                sh '''
                    set -e

                    kubectl patch service shopping-service \
                        --type=merge \
                        -p '{"spec":{"selector":{"app":"shopping","environment":"'"$PATCH_ENV"'"}}}'

                    echo "Checking Service after rollback..."
                    kubectl get service shopping-service \
                        -o jsonpath='{.spec.selector}'
                    echo ""

                    kubectl get endpoints shopping-service
                '''
            }
            echo "Rollback command completed."
        } else {
            echo "No previous environment to restore."
            echo "First deployment requires investigation."
        }

        throw err
    }
                
}