def subsets(nums):

    result = []

    def backtrack(index, current):

        if index == len(nums):
            result.append(current.copy())
            return

        # Choice 1: Include current number
        current.append(nums[index])
        backtrack(index + 1, current)

        # Undo the choice
        current.pop()

        # Choice 2: Exclude current number
        backtrack(index + 1, current)

    backtrack(0, [])

    return result

print(subsets([1, 2, 3]))