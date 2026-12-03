def call(){
    def serviceExists = sh(
        script: "kubectl get service shopping-service",
        returnStatus: true
    )

    if (serviceExists != 0) {
        echo "First deployment detected!"

        env.FIRST_DEPLOYMENT = 'true'
        env.ACTIVE_ENV = 'none'
        env.TARGET_ENV = 'blue'

    } else {
        echo "Existing deployment detected!"

        env.FIRST_DEPLOYMENT = 'false'

        env.ACTIVE_ENV = sh(
            script: "kubectl get service shopping-service -o jsonpath='{.spec.selector.environment}'",
            returnStdout: true
        ).trim()

        if (env.ACTIVE_ENV == 'blue') {
            env.TARGET_ENV = 'green'
        } else if (env.ACTIVE_ENV == 'green') {
            env.TARGET_ENV = 'blue'
        } else {
            error("Unknown environment: ${env.ACTIVE_ENV}")
        }
    }

    env.TARGET_DEPLOYMENT = "${env.TARGET_ENV}-deployment"
    env.TARGET_MANIFEST = "blue-green-k8s/${env.TARGET_ENV}-deployment.yaml"

    echo "First Deployment: ${env.FIRST_DEPLOYMENT}"
    echo "Active: ${env.ACTIVE_ENV}"
    echo "Target: ${env.TARGET_ENV}"

}