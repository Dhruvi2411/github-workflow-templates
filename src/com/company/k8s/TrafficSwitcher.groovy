package com.company.kubernetes

class TrafficSwitcher implements {

    def steps

    TrafficSwitcher(steps) {
        this.steps = steps
    }

    def switchTraffic() {

        def previous = steps.env.ACTIVE_ENV
        def target = steps.env.TARGET_ENV
        def firstDeployment = (steps.env.FIRST_DEPLOYMENT == 'true')

        try {

            if (firstDeployment) {
                steps.echo "First deployment detected!"

                createDeployments()
            }

            steps.withEnv(["PATCH_ENV=${target}"]) {
                switchService()
                verifyTraffic()
            }

        } catch (err) {

            steps.echo "Traffic switching failed!"

            if (!firstDeployment && previous in ['blue', 'green']) {
                rollback(previous)
            } else {
                steps.echo "No previous environment to restore."
            }

            throw err
        }
    }

    private def createDeployments() {
        // Move your first deployment shell script here
    }

    private def switchService() {
        // Move your kubectl patch shell script here
    }

    private def verifyTraffic() {
        // Move your endpoint and health-check shell scripts here
    }

    private def rollback(String previous) {
        // Move your rollback shell script here
    }
}
