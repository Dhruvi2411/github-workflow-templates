def call() {
    sh '''
        set -e

        echo "Active environment: $TARGET_ENV"

        kubectl get pods -l app=shopping -o wide

        echo "Checking Service selector..."
        kubectl get service shopping-service \
            -o jsonpath='{.spec.selector}'
        echo ""

        echo "Checking Service endpoints..."
        kubectl get endpoints shopping-service

        echo "Testing application response..."
        curl -fsS "http://$(minikube ip):30080/" -o /dev/null

        echo "SUCCESS: Final deployment verification completed!"
    '''
}