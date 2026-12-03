def call(){
    sh '''
        set -e

        echo "Validating Blue Deployment..."
        kubectl apply --dry-run=server \
            -f blue-green-k8s/blue-deployment.yaml

        echo "Validating Green Deployment..."
        kubectl apply --dry-run=server \
            -f blue-green-k8s/green-deployment.yaml

        echo "Valida    ting Kubernetes Service..."
        kubectl apply --dry-run=server \
            -f blue-green-k8s/service.yaml

        echo "All Kubernetes YAML files validated successfully!"
    '''
}