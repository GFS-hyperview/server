@param org.example.UIState state

<view xmlns="https://hyperview.org/hyperview" id="todoapp" style="todoapp">
    <view style="header">
        <text style="title">todos</text>
        <form style="form">
            <text-field name="text_of_new_todo" placeholder="What needs to be done?" style="new-todo"/>
            <view style="add-button">
                <behavior trigger="press" action="replace" target="todoapp" href="/todos/new" verb="post"/>
                <text style="add-button-text">Add</text>
            </view>
        </form>
    </view>
    <list style="todo-list">
        @for (org.example.ToDo todo : state.selectedToDos())
            @template.toDo(toDo = todo)
        @endfor
    </list>
    <view style="footer">
        <text style="todo-count">${state.displayOfActiveToDos()}</text>
        <view style="filters">
            @for(String filter : java.util.List.of("All", "Active", "Completed"))
                @if (state.selectedFilter().equals(filter))
                    <view style="filter-selected">
                        <text style="filter-text">${filter}</text>
                    </view>
                @else
                    <view style="filter">
                        <behavior trigger="press" action="replace" target="todoapp" href="${"/todos/setFilter/" + filter}" verb="post"/>
                        <text style="filter-text">${filter}</text>
                    </view>
                @endif
            @endfor
        </view>
        <view>
            <behavior trigger="press" action="replace" target="todoapp" href="/todos/clearCompletedToDos" verb="post"/>
            <text style="clear-completed-text">Clear completed</text>
        </view>
    </view>
</view>
