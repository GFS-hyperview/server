@param org.example.ToDo todo
@param boolean editing

<doc xmlns="https://hyperview.org/hyperview">
    <screen id="todo-detail">
        @template.app.styles()
        <body style="Body" scroll="true">
            <view id="todoapp">
                @if (editing)
                    @template.app.editingForm(todo = todo)
                @else
                    @template.app.toDo(toDo = todo)
                @endif
            </view>
        </body>
    </screen>
</doc>
