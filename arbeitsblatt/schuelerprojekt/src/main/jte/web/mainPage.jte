@param org.example.UIState state

<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="utf-8">
    <meta name="viewport" content="width=device-width, initial-scale=1">
    <title>ToDo-App</title>
    <script src="/webjars/htmx.org/2.0.8/dist/htmx.min.js"></script>
    <link rel="stylesheet" href="/webjars/todomvc-app-css/2.4.3/index.css" type="text/css">
</head>
<body>
<section class="todoapp" id="todoapp">
    @template.web.app(state = state)
</section>
</body>
</html>
