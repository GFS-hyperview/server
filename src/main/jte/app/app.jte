@param org.example.UIState state

<view xmlns="https://hyperview.org/hyperview" id="todoapp">
    <text style="Heading">todos</text>
    <view style="Card">
        <form id="new-todo">
            <text-field style="Input" name="text_of_new_todo" placeholder="What needs to be done?">
                <behavior trigger="submit" verb="post" href="/todos/new" action="replace" target="todoapp" />
            </text-field>
            <text style="Action" verb="post" href="/todos/new" action="replace" target="todoapp">Add</text>
        </form>
        <view id="todo-list">
            @for (org.example.ToDo todo : state.selectedToDos())
                @template.app.toDo(toDo = todo)
            @endfor
        </view>
        <text style="Count">${state.displayOfActiveToDos()}</text>
        <view style="Filters">
            @for (String filter : java.util.List.of("All", "Active", "Completed"))
                <text style="${state.selectedFilter().equals(filter) ? "Action Selected" : "Action"}"
                      verb="post" href="${"/todos/setFilter/" + filter}"
                      action="replace" target="todoapp">${filter}</text>
            @endfor
        </view>
        <text style="Action" verb="post" href="/todos/clearCompletedToDos"
              action="replace" target="todoapp">Clear completed</text>
    </view>
</view>
