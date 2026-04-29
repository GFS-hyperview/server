@import org.example.ToDo
@param ToDo toDo

<item xmlns="https://hyperview.org/hyperview" key="${String.valueOf(toDo.id())}" id="${"todo" + toDo.id()}" style="todo-item">
    <view style="toggle">
        <behavior trigger="press" action="replace" target="todoapp" href="${"/todos/" + toDo.id() + "/update-status"}" verb="post"/>
        @if (toDo.completed())
            <text style="toggle-text-completed">[x]</text>
        @else
            <text style="toggle-text">[ ]</text>
        @endif
    </view>
    <view style="todo-label">
        <behavior trigger="press" action="replace" target="${"todo" + toDo.id()}" href="${"/todos/" + toDo.id() + "/edit"}" verb="get"/>
        @if (toDo.completed())
            <text style="todo-text-completed">${toDo.text()}</text>
        @else
            <text style="todo-text">${toDo.text()}</text>
        @endif
    </view>
    <view style="destroy">
        <behavior trigger="press" action="replace" target="todoapp" href="${"/todos/" + toDo.id() + "/delete"}" verb="post"/>
        <text style="destroy-text">x</text>
    </view>
</item>
