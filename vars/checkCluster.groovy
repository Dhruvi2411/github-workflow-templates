def call() {
    sh '''
        echo "Checking kubectl..."
        kubectl version --client

        echo "Checking Minikube nodes..."
        kubectl get pods --all-namespaces

        echo "Checking deployments..."
        kubectl get deployments
    '''
}