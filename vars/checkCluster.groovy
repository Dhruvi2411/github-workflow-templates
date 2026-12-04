def call() {
    // def status = sh(
    //     sctipt: 'kubectl version --client'
    //     returnStdout: true
    // ).trim()

    // echo status

    sh '''
        echo "Checking kubectl..."
        kubectl version --client

        echo "Checking Minikube nodes..."
        kubectl get pods --all-namespaces

        echo "Checking deployments..."
        kubectl get deployments
    '''
}