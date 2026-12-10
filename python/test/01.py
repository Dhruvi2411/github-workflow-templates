
def analyze_logs():

    info_count = 0
    error_count = 0
    warning_count = 0

    error_messages = []

    with open("app.log", "r") as file:

        for line in file:

            line = line.strip()

            if line.startswith("INFO"):
                info_count += 1

            elif line.startswith("ERROR"):
                error_count += 1
                error_messages.append(line)

            elif line.startswith("WARNING"):
                warning_count += 1

    print("INFO:", info_count)
    print("ERROR:", error_count)
    print("WARNING:", warning_count)

    print("\nError Messages:")

    for error in error_messages:
        print(error)

    print("\nTotal Errors:", error_count)

analyze_logs()
